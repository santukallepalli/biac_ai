import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AssignPrivilegesComponent } from './assign-privileges.component';

describe('AssignPrivilegesComponent', () => {
  let component: AssignPrivilegesComponent;
  let fixture: ComponentFixture<AssignPrivilegesComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ AssignPrivilegesComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssignPrivilegesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
