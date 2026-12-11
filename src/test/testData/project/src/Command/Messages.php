<?php

namespace App\Command;

final class CreateUser {}
final class DeleteUser
{
    public function __construct(public int $id) {}
}
final class RenameUser {}
final class LegacyCommand {}
final class ArchiveUser {}
final class Orphan {}
