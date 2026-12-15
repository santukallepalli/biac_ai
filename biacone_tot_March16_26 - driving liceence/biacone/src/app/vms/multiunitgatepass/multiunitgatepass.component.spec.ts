import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MultiunitgatepassComponent } from './multiunitgatepass.component';

describe('MultiunitgatepassComponent', () => {
  let component: MultiunitgatepassComponent;
  let fixture: ComponentFixture<MultiunitgatepassComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MultiunitgatepassComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MultiunitgatepassComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
